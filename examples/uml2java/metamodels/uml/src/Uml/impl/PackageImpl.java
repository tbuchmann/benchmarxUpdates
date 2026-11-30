/**
 */
package Uml.impl;

import Uml.PackageableElement;
import Uml.UmlPackage;

import java.util.Collection;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

import org.eclipse.emf.ecore.util.EObjectContainmentEList;
import org.eclipse.emf.ecore.util.EObjectContainmentWithInverseEList;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.util.InternalEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Package</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link Uml.impl.PackageImpl#getNestedPackages <em>Nested Packages</em>}</li>
 *   <li>{@link Uml.impl.PackageImpl#getNestingPackage <em>Nesting Package</em>}</li>
 *   <li>{@link Uml.impl.PackageImpl#getPackagedElements <em>Packaged Elements</em>}</li>
 * </ul>
 *
 * @generated
 */
public class PackageImpl extends NamedElementImpl implements Uml.Package {
	/**
	 * The cached value of the '{@link #getNestedPackages() <em>Nested Packages</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getNestedPackages()
	 * @generated
	 * @ordered
	 */
	protected EList<Uml.Package> nestedPackages;

	/**
	 * The cached value of the '{@link #getPackagedElements() <em>Packaged Elements</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getPackagedElements()
	 * @generated
	 * @ordered
	 */
	protected EList<PackageableElement> packagedElements;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected PackageImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return UmlPackage.Literals.PACKAGE;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Uml.Package> getNestedPackages() {
		if (nestedPackages == null) {
			nestedPackages = new EObjectContainmentWithInverseEList<Uml.Package>(Uml.Package.class, this, UmlPackage.PACKAGE__NESTED_PACKAGES, UmlPackage.PACKAGE__NESTING_PACKAGE);
		}
		return nestedPackages;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Uml.Package getNestingPackage() {
		if (eContainerFeatureID() != UmlPackage.PACKAGE__NESTING_PACKAGE) return null;
		return (Uml.Package)eInternalContainer();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public NotificationChain basicSetNestingPackage(Uml.Package newNestingPackage, NotificationChain msgs) {
		msgs = eBasicSetContainer((InternalEObject)newNestingPackage, UmlPackage.PACKAGE__NESTING_PACKAGE, msgs);
		return msgs;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setNestingPackage(Uml.Package newNestingPackage) {
		if (newNestingPackage != eInternalContainer() || (eContainerFeatureID() != UmlPackage.PACKAGE__NESTING_PACKAGE && newNestingPackage != null)) {
			if (EcoreUtil.isAncestor(this, newNestingPackage))
				throw new IllegalArgumentException("Recursive containment not allowed for " + toString());
			NotificationChain msgs = null;
			if (eInternalContainer() != null)
				msgs = eBasicRemoveFromContainer(msgs);
			if (newNestingPackage != null)
				msgs = ((InternalEObject)newNestingPackage).eInverseAdd(this, UmlPackage.PACKAGE__NESTED_PACKAGES, Uml.Package.class, msgs);
			msgs = basicSetNestingPackage(newNestingPackage, msgs);
			if (msgs != null) msgs.dispatch();
		}
		else if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, UmlPackage.PACKAGE__NESTING_PACKAGE, newNestingPackage, newNestingPackage));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<PackageableElement> getPackagedElements() {
		if (packagedElements == null) {
			packagedElements = new EObjectContainmentEList<PackageableElement>(PackageableElement.class, this, UmlPackage.PACKAGE__PACKAGED_ELEMENTS);
		}
		return packagedElements;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@SuppressWarnings("unchecked")
	@Override
	public NotificationChain eInverseAdd(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case UmlPackage.PACKAGE__NESTED_PACKAGES:
				return ((InternalEList<InternalEObject>)(InternalEList<?>)getNestedPackages()).basicAdd(otherEnd, msgs);
			case UmlPackage.PACKAGE__NESTING_PACKAGE:
				if (eInternalContainer() != null)
					msgs = eBasicRemoveFromContainer(msgs);
				return basicSetNestingPackage((Uml.Package)otherEnd, msgs);
		}
		return super.eInverseAdd(otherEnd, featureID, msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case UmlPackage.PACKAGE__NESTED_PACKAGES:
				return ((InternalEList<?>)getNestedPackages()).basicRemove(otherEnd, msgs);
			case UmlPackage.PACKAGE__NESTING_PACKAGE:
				return basicSetNestingPackage(null, msgs);
			case UmlPackage.PACKAGE__PACKAGED_ELEMENTS:
				return ((InternalEList<?>)getPackagedElements()).basicRemove(otherEnd, msgs);
		}
		return super.eInverseRemove(otherEnd, featureID, msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eBasicRemoveFromContainerFeature(NotificationChain msgs) {
		switch (eContainerFeatureID()) {
			case UmlPackage.PACKAGE__NESTING_PACKAGE:
				return eInternalContainer().eInverseRemove(this, UmlPackage.PACKAGE__NESTED_PACKAGES, Uml.Package.class, msgs);
		}
		return super.eBasicRemoveFromContainerFeature(msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case UmlPackage.PACKAGE__NESTED_PACKAGES:
				return getNestedPackages();
			case UmlPackage.PACKAGE__NESTING_PACKAGE:
				return getNestingPackage();
			case UmlPackage.PACKAGE__PACKAGED_ELEMENTS:
				return getPackagedElements();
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
			case UmlPackage.PACKAGE__NESTED_PACKAGES:
				getNestedPackages().clear();
				getNestedPackages().addAll((Collection<? extends Uml.Package>)newValue);
				return;
			case UmlPackage.PACKAGE__NESTING_PACKAGE:
				setNestingPackage((Uml.Package)newValue);
				return;
			case UmlPackage.PACKAGE__PACKAGED_ELEMENTS:
				getPackagedElements().clear();
				getPackagedElements().addAll((Collection<? extends PackageableElement>)newValue);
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
			case UmlPackage.PACKAGE__NESTED_PACKAGES:
				getNestedPackages().clear();
				return;
			case UmlPackage.PACKAGE__NESTING_PACKAGE:
				setNestingPackage((Uml.Package)null);
				return;
			case UmlPackage.PACKAGE__PACKAGED_ELEMENTS:
				getPackagedElements().clear();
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
			case UmlPackage.PACKAGE__NESTED_PACKAGES:
				return nestedPackages != null && !nestedPackages.isEmpty();
			case UmlPackage.PACKAGE__NESTING_PACKAGE:
				return getNestingPackage() != null;
			case UmlPackage.PACKAGE__PACKAGED_ELEMENTS:
				return packagedElements != null && !packagedElements.isEmpty();
		}
		return super.eIsSet(featureID);
	}

} //PackageImpl
