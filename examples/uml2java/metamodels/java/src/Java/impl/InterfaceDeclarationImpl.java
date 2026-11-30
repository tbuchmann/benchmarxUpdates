/**
 */
package Java.impl;

import Java.ClassOrInterfaceType;
import Java.InterfaceDeclaration;
import Java.JavaPackage;

import java.util.Collection;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.common.notify.NotificationChain;
import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;

import org.eclipse.emf.ecore.InternalEObject;
import org.eclipse.emf.ecore.impl.ENotificationImpl;

import org.eclipse.emf.ecore.util.EObjectContainmentEList;
import org.eclipse.emf.ecore.util.InternalEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Interface Declaration</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link Java.impl.InterfaceDeclarationImpl#isIsAnnotation <em>Is Annotation</em>}</li>
 *   <li>{@link Java.impl.InterfaceDeclarationImpl#getExtendedInterfaces <em>Extended Interfaces</em>}</li>
 * </ul>
 *
 * @generated
 */
public class InterfaceDeclarationImpl extends TypeDeclarationImpl implements InterfaceDeclaration {
	/**
	 * The default value of the '{@link #isIsAnnotation() <em>Is Annotation</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isIsAnnotation()
	 * @generated
	 * @ordered
	 */
	protected static final boolean IS_ANNOTATION_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isIsAnnotation() <em>Is Annotation</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isIsAnnotation()
	 * @generated
	 * @ordered
	 */
	protected boolean isAnnotation = IS_ANNOTATION_EDEFAULT;

	/**
	 * The cached value of the '{@link #getExtendedInterfaces() <em>Extended Interfaces</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getExtendedInterfaces()
	 * @generated
	 * @ordered
	 */
	protected EList<ClassOrInterfaceType> extendedInterfaces;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected InterfaceDeclarationImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return JavaPackage.Literals.INTERFACE_DECLARATION;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isIsAnnotation() {
		return isAnnotation;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setIsAnnotation(boolean newIsAnnotation) {
		boolean oldIsAnnotation = isAnnotation;
		isAnnotation = newIsAnnotation;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, JavaPackage.INTERFACE_DECLARATION__IS_ANNOTATION, oldIsAnnotation, isAnnotation));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<ClassOrInterfaceType> getExtendedInterfaces() {
		if (extendedInterfaces == null) {
			extendedInterfaces = new EObjectContainmentEList<ClassOrInterfaceType>(ClassOrInterfaceType.class, this, JavaPackage.INTERFACE_DECLARATION__EXTENDED_INTERFACES);
		}
		return extendedInterfaces;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case JavaPackage.INTERFACE_DECLARATION__EXTENDED_INTERFACES:
				return ((InternalEList<?>)getExtendedInterfaces()).basicRemove(otherEnd, msgs);
		}
		return super.eInverseRemove(otherEnd, featureID, msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case JavaPackage.INTERFACE_DECLARATION__IS_ANNOTATION:
				return isIsAnnotation();
			case JavaPackage.INTERFACE_DECLARATION__EXTENDED_INTERFACES:
				return getExtendedInterfaces();
		}
		return super.eGet(featureID, resolve, coreType);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void eSet(int featureID, Object newValue) {
		switch (featureID) {
			case JavaPackage.INTERFACE_DECLARATION__IS_ANNOTATION:
				setIsAnnotation((Boolean)newValue);
				return;
			case JavaPackage.INTERFACE_DECLARATION__EXTENDED_INTERFACES:
				getExtendedInterfaces().clear();
				getExtendedInterfaces().addAll((Collection<? extends ClassOrInterfaceType>)newValue);
				return;
		}
		super.eSet(featureID, newValue);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void eUnset(int featureID) {
		switch (featureID) {
			case JavaPackage.INTERFACE_DECLARATION__IS_ANNOTATION:
				setIsAnnotation(IS_ANNOTATION_EDEFAULT);
				return;
			case JavaPackage.INTERFACE_DECLARATION__EXTENDED_INTERFACES:
				getExtendedInterfaces().clear();
				return;
		}
		super.eUnset(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean eIsSet(int featureID) {
		switch (featureID) {
			case JavaPackage.INTERFACE_DECLARATION__IS_ANNOTATION:
				return isAnnotation != IS_ANNOTATION_EDEFAULT;
			case JavaPackage.INTERFACE_DECLARATION__EXTENDED_INTERFACES:
				return extendedInterfaces != null && !extendedInterfaces.isEmpty();
		}
		return super.eIsSet(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String toString() {
		if (eIsProxy()) return super.toString();

		StringBuilder result = new StringBuilder(super.toString());
		result.append(" (isAnnotation: ");
		result.append(isAnnotation);
		result.append(')');
		return result.toString();
	}

} //InterfaceDeclarationImpl
