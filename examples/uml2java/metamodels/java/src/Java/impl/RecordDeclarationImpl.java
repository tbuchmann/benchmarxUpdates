/**
 */
package Java.impl;

import Java.ClassOrInterfaceType;
import Java.JavaPackage;
import Java.RecordComponent;
import Java.RecordDeclaration;

import java.util.Collection;

import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.util.EObjectContainmentEList;
import org.eclipse.emf.ecore.util.InternalEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Record Declaration</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link Java.impl.RecordDeclarationImpl#getRecordComponents <em>Record Components</em>}</li>
 *   <li>{@link Java.impl.RecordDeclarationImpl#getImplementsInterfaces <em>Implements Interfaces</em>}</li>
 * </ul>
 *
 * @generated
 */
public class RecordDeclarationImpl extends TypeDeclarationImpl implements RecordDeclaration {
	/**
	 * The cached value of the '{@link #getRecordComponents() <em>Record Components</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getRecordComponents()
	 * @generated
	 * @ordered
	 */
	protected EList<RecordComponent> recordComponents;

	/**
	 * The cached value of the '{@link #getImplementsInterfaces() <em>Implements Interfaces</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getImplementsInterfaces()
	 * @generated
	 * @ordered
	 */
	protected EList<ClassOrInterfaceType> implementsInterfaces;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected RecordDeclarationImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return JavaPackage.Literals.RECORD_DECLARATION;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<RecordComponent> getRecordComponents() {
		if (recordComponents == null) {
			recordComponents = new EObjectContainmentEList<RecordComponent>(RecordComponent.class, this, JavaPackage.RECORD_DECLARATION__RECORD_COMPONENTS);
		}
		return recordComponents;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<ClassOrInterfaceType> getImplementsInterfaces() {
		if (implementsInterfaces == null) {
			implementsInterfaces = new EObjectContainmentEList<ClassOrInterfaceType>(ClassOrInterfaceType.class, this, JavaPackage.RECORD_DECLARATION__IMPLEMENTS_INTERFACES);
		}
		return implementsInterfaces;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case JavaPackage.RECORD_DECLARATION__RECORD_COMPONENTS:
				return ((InternalEList<?>)getRecordComponents()).basicRemove(otherEnd, msgs);
			case JavaPackage.RECORD_DECLARATION__IMPLEMENTS_INTERFACES:
				return ((InternalEList<?>)getImplementsInterfaces()).basicRemove(otherEnd, msgs);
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
			case JavaPackage.RECORD_DECLARATION__RECORD_COMPONENTS:
				return getRecordComponents();
			case JavaPackage.RECORD_DECLARATION__IMPLEMENTS_INTERFACES:
				return getImplementsInterfaces();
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
			case JavaPackage.RECORD_DECLARATION__RECORD_COMPONENTS:
				getRecordComponents().clear();
				getRecordComponents().addAll((Collection<? extends RecordComponent>)newValue);
				return;
			case JavaPackage.RECORD_DECLARATION__IMPLEMENTS_INTERFACES:
				getImplementsInterfaces().clear();
				getImplementsInterfaces().addAll((Collection<? extends ClassOrInterfaceType>)newValue);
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
			case JavaPackage.RECORD_DECLARATION__RECORD_COMPONENTS:
				getRecordComponents().clear();
				return;
			case JavaPackage.RECORD_DECLARATION__IMPLEMENTS_INTERFACES:
				getImplementsInterfaces().clear();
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
			case JavaPackage.RECORD_DECLARATION__RECORD_COMPONENTS:
				return recordComponents != null && !recordComponents.isEmpty();
			case JavaPackage.RECORD_DECLARATION__IMPLEMENTS_INTERFACES:
				return implementsInterfaces != null && !implementsInterfaces.isEmpty();
		}
		return super.eIsSet(featureID);
	}

} //RecordDeclarationImpl
